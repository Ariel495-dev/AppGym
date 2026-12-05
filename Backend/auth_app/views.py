from django.contrib.auth import authenticate
from django.db.models import Avg
from rest_framework import status
from rest_framework.authtoken.models import Token
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response
from rest_framework.throttling import ScopedRateThrottle
from rest_framework.views import APIView

from .models import Routine, WorkoutSession, WorkoutSet
from .serializers import (
    LoginSerializer,
    RegisterSerializer,
    RoutineSerializer,
    WorkoutSessionSerializer,
    WorkoutSetHistorySerializer,
)


def _auth_response(user, token, http_status=status.HTTP_200_OK):
    return Response({
        'success': True,
        'user_id': user.id,
        'username': user.username,
        'session_token': token.key,
    }, status=http_status)


class RegisterView(APIView):
    authentication_classes = []
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = RegisterSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        user = serializer.save()
        token, _ = Token.objects.get_or_create(user=user)
        return _auth_response(user, token, status.HTTP_201_CREATED)


class LoginView(APIView):
    authentication_classes = []
    permission_classes = [AllowAny]
    throttle_classes = [ScopedRateThrottle]
    throttle_scope = 'login'

    def post(self, request):
        serializer = LoginSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)

        user = authenticate(
            request,
            username=serializer.validated_data['username'],
            password=serializer.validated_data['password'],
        )
        if user is None:
            return Response(
                {'success': False, 'error': 'Credenciales inválidas'},
                status=status.HTTP_401_UNAUTHORIZED,
            )

        token, _ = Token.objects.get_or_create(user=user)
        return _auth_response(user, token)


class VerifyTokenView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        return Response({
            'valid': True,
            'user_id': request.user.id,
            'username': request.user.username,
        })


class LogoutView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        request.auth.delete()
        return Response({'success': True, 'message': 'Sesión cerrada'})


class DeleteAccountView(APIView):
    permission_classes = [IsAuthenticated]

    def delete(self, request):
        user = request.user
        Token.objects.filter(user=user).delete()
        user.delete()
        return Response({
            'success': True,
            'message': 'Cuenta eliminada',
        })


class RoutineListCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        routines = Routine.objects.filter(user=request.user).prefetch_related('exercises')
        return Response(RoutineSerializer(routines, many=True).data)

    def post(self, request):
        serializer = RoutineSerializer(data=request.data, context={'request': request})
        serializer.is_valid(raise_exception=True)
        serializer.save()
        return Response(serializer.data, status=status.HTTP_201_CREATED)


class RoutineDetailView(APIView):
    permission_classes = [IsAuthenticated]

    def get_object(self, request, routine_id):
        try:
            return Routine.objects.prefetch_related('exercises').get(
                id=routine_id, user=request.user
            )
        except Routine.DoesNotExist:
            return None

    def get(self, request, routine_id):
        routine = self.get_object(request, routine_id)
        if routine is None:
            return Response({'error': 'Rutina no encontrada'}, status=status.HTTP_404_NOT_FOUND)
        return Response(RoutineSerializer(routine).data)

    def put(self, request, routine_id):
        routine = self.get_object(request, routine_id)
        if routine is None:
            return Response({'error': 'Rutina no encontrada'}, status=status.HTTP_404_NOT_FOUND)
        serializer = RoutineSerializer(routine, data=request.data, context={'request': request})
        serializer.is_valid(raise_exception=True)
        serializer.save()
        return Response(serializer.data)

    def delete(self, request, routine_id):
        routine = self.get_object(request, routine_id)
        if routine is None:
            return Response({'error': 'Rutina no encontrada'}, status=status.HTTP_404_NOT_FOUND)
        routine.delete()
        return Response(status=status.HTTP_204_NO_CONTENT)


class WorkoutSessionCreateView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        serializer = WorkoutSessionSerializer(data=request.data, context={'request': request})
        serializer.is_valid(raise_exception=True)
        serializer.save()
        return Response(serializer.data, status=status.HTTP_201_CREATED)


class WorkoutSessionListView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        sessions = WorkoutSession.objects.filter(user=request.user).select_related('routine')
        data = [
            {
                'id': s.id,
                'routine_id': s.routine_id,
                'routine_name': s.routine.name,
                'date': s.date.isoformat(),
            }
            for s in sessions
        ]
        return Response(data)


class RoutineHistoryView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request, routine_id):
        if not Routine.objects.filter(id=routine_id, user=request.user).exists():
            return Response({'error': 'Rutina no encontrada'}, status=status.HTTP_404_NOT_FOUND)

        sets = WorkoutSet.objects.filter(
            session__routine_id=routine_id,
            session__user=request.user
        ).select_related('exercise', 'session').order_by('-session__date', 'exercise__order', 'set_number')

        serializer = WorkoutSetHistorySerializer(sets, many=True)
        return Response(serializer.data)


class RoutineProgressView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request, routine_id):
        if not Routine.objects.filter(id=routine_id, user=request.user).exists():
            return Response({'error': 'Rutina no encontrada'}, status=status.HTTP_404_NOT_FOUND)

        sets = WorkoutSet.objects.filter(
            session__routine_id=routine_id,
            session__user=request.user
        ).select_related('exercise', 'session').order_by('session__date')

        data = {}

        for ws in sets:
            ex_name = ws.exercise.name
            date_str = ws.session.date.isoformat()

            # Fórmula de Epley: Peso * (1 + Reps / 30)
            epley = float(ws.weight) * (1.0 + (ws.reps / 30.0))

            if ex_name not in data:
                data[ex_name] = {}
            if date_str not in data[ex_name]:
                data[ex_name][date_str] = []

            data[ex_name][date_str].append(epley)

        result = []
        for ex_name, dates in data.items():
            for date_str, epleys in dates.items():
                avg_epley = sum(epleys) / len(epleys)
                result.append({
                    'exercise_name': ex_name,
                    'date': date_str,
                    'performance': round(avg_epley, 2)
                })

        return Response(result)