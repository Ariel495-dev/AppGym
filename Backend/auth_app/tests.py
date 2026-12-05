from django.urls import reverse
from rest_framework import status
from rest_framework.test import APITestCase

from .models import User

PASSWORD = 'ClaveSegura123!'


class AuthFlowTests(APITestCase):

    def _register(self, username='ariel'):
        return self.client.post(reverse('register'), {
            'username': username,
            'password': PASSWORD,
            'password_confirm': PASSWORD,
        }, format='json')

    def test_register_returns_token_and_hashes_password(self):
        response = self._register()
        self.assertEqual(response.status_code, status.HTTP_201_CREATED)
        self.assertIn('session_token', response.data)

        user = User.objects.get(username='ariel')
        self.assertNotEqual(user.password, PASSWORD)
        self.assertTrue(user.password.startswith('pbkdf2_sha256$'))

    def test_register_rejects_different_passwords(self):
        response = self.client.post(reverse('register'), {
            'username': 'ariel',
            'password': PASSWORD,
            'password_confirm': 'otra',
        }, format='json')
        self.assertEqual(response.status_code, status.HTTP_400_BAD_REQUEST)

    def test_login_ok_and_wrong_password(self):
        self._register()

        ok = self.client.post(reverse('login'), {
            'username': 'ariel', 'password': PASSWORD,
        }, format='json')
        self.assertEqual(ok.status_code, status.HTTP_200_OK)
        self.assertIn('session_token', ok.data)

        bad = self.client.post(reverse('login'), {
            'username': 'ariel', 'password': 'incorrecta',
        }, format='json')
        self.assertEqual(bad.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_verify_and_logout(self):
        token = self._register().data['session_token']

        self.client.credentials(HTTP_AUTHORIZATION=f'Bearer {token}')
        self.assertEqual(self.client.get(reverse('verify')).status_code, status.HTTP_200_OK)

        self.assertEqual(self.client.post(reverse('logout')).status_code, status.HTTP_200_OK)
        self.assertEqual(self.client.get(reverse('verify')).status_code, status.HTTP_401_UNAUTHORIZED)

    def test_verify_without_token_is_rejected(self):
        self.assertEqual(self.client.get(reverse('verify')).status_code, status.HTTP_401_UNAUTHORIZED)