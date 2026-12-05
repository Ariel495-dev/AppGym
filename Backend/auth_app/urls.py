from django.urls import path
from . import views

urlpatterns = [
    path('register/', views.RegisterView.as_view(), name='register'),
    path('login/', views.LoginView.as_view(), name='login'),
    path('verify/', views.VerifyTokenView.as_view(), name='verify'),
    path('logout/', views.LogoutView.as_view(), name='logout'),
    path('delete/', views.DeleteAccountView.as_view(), name='delete-account'),

    path('routines/', views.RoutineListCreateView.as_view(), name='routine-list'),
    path('routines/<int:routine_id>/', views.RoutineDetailView.as_view(), name='routine-detail'),
    path('routines/<int:routine_id>/history/', views.RoutineHistoryView.as_view(), name='routine-history'),
    path('routines/<int:routine_id>/progress/', views.RoutineProgressView.as_view(), name='routine-progress'),

    path('sessions/', views.WorkoutSessionListView.as_view(), name='session-list'),
    path('sessions/create/', views.WorkoutSessionCreateView.as_view(), name='session-create'),
]