from django.contrib.auth import get_user_model
from django.contrib.auth.password_validation import validate_password
from django.core.exceptions import ValidationError as DjangoValidationError
from rest_framework import serializers

from .models import Routine, RoutineExercise, WorkoutSession, WorkoutSet

User = get_user_model()


class RegisterSerializer(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True, style={'input_type': 'password'})
    password_confirm = serializers.CharField(write_only=True, style={'input_type': 'password'})

    class Meta:
        model = User
        fields = ['username', 'email', 'password', 'password_confirm']
        extra_kwargs = {'email': {'required': False}}

    def validate_username(self, value):
        if User.objects.filter(username=value).exists():
            raise serializers.ValidationError('Ese nombre de usuario ya existe')
        return value

    def validate(self, data):
        if data['password'] != data['password_confirm']:
            raise serializers.ValidationError(
                {'password_confirm': 'Las contraseñas no coinciden'}
            )
        try:
            validate_password(data['password'], user=User(username=data['username']))
        except DjangoValidationError as exc:
            raise serializers.ValidationError({'password': list(exc.messages)})
        return data

    def create(self, validated_data):
        validated_data.pop('password_confirm')
        return User.objects.create_user(**validated_data)


class LoginSerializer(serializers.Serializer):
    username = serializers.CharField()
    password = serializers.CharField(write_only=True, style={'input_type': 'password'})


class RoutineExerciseSerializer(serializers.ModelSerializer):
    class Meta:
        model = RoutineExercise
        fields = ['id', 'name', 'order']


class RoutineSerializer(serializers.ModelSerializer):
    exercises = RoutineExerciseSerializer(many=True)

    class Meta:
        model = Routine
        fields = ['id', 'name', 'created_at', 'exercises']
        read_only_fields = ['id', 'created_at']

    def create(self, validated_data):
        exercises_data = validated_data.pop('exercises', [])
        user = self.context['request'].user
        routine = Routine.objects.create(user=user, **validated_data)
        for index, exercise_data in enumerate(exercises_data):
            RoutineExercise.objects.create(
                routine=routine,
                name=exercise_data['name'],
                order=exercise_data.get('order', index),
            )
        return routine

    def update(self, instance, validated_data):
        instance.name = validated_data.get('name', instance.name)
        instance.save()

        exercises_data = validated_data.pop('exercises', None)
        if exercises_data is not None:
            instance.exercises.all().delete()
            for index, exercise_data in enumerate(exercises_data):
                RoutineExercise.objects.create(
                    routine=instance,
                    name=exercise_data['name'],
                    order=exercise_data.get('order', index),
                )
        return instance


class WorkoutSetSerializer(serializers.ModelSerializer):
    class Meta:
        model = WorkoutSet
        fields = ['id', 'exercise', 'set_number', 'weight', 'reps']


class WorkoutSetInputSerializer(serializers.Serializer):
    exercise_id = serializers.IntegerField()
    set_number = serializers.IntegerField(min_value=1)
    weight = serializers.DecimalField(max_digits=6, decimal_places=2)
    reps = serializers.IntegerField(min_value=1)


class WorkoutSessionSerializer(serializers.ModelSerializer):
    sets = WorkoutSetInputSerializer(many=True, write_only=True)
    routine_name = serializers.CharField(source='routine.name', read_only=True)

    class Meta:
        model = WorkoutSession
        fields = ['id', 'routine', 'routine_name', 'date', 'created_at', 'sets']
        read_only_fields = ['id', 'created_at', 'routine_name']

    def validate_routine(self, routine):
        if routine.user_id != self.context['request'].user.id:
            raise serializers.ValidationError('Rutina no encontrada')
        return routine

    def create(self, validated_data):
        sets_data = validated_data.pop('sets', [])
        user = self.context['request'].user
        session = WorkoutSession.objects.create(user=user, **validated_data)

        exercise_ids = {s['exercise_id'] for s in sets_data}
        valid_exercises = RoutineExercise.objects.filter(
            routine=session.routine, id__in=exercise_ids
        )
        valid_map = {ex.id: ex for ex in valid_exercises}

        for set_data in sets_data:
            exercise = valid_map.get(set_data['exercise_id'])
            if exercise is None:
                raise serializers.ValidationError(
                    {'sets': f'Ejercicio {set_data["exercise_id"]} no pertenece a la rutina'}
                )
            WorkoutSet.objects.create(
                session=session,
                exercise=exercise,
                set_number=set_data['set_number'],
                weight=set_data['weight'],
                reps=set_data['reps'],
            )
        return session


class WorkoutSetHistorySerializer(serializers.ModelSerializer):
    exercise_name = serializers.CharField(source='exercise.name', read_only=True)
    date = serializers.DateField(source='session.date', read_only=True)

    class Meta:
        model = WorkoutSet
        fields = ['id', 'exercise_name', 'date', 'set_number', 'weight', 'reps']