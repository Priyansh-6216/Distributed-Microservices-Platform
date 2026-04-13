import pytest
import os
from app import app, db, Notification

@pytest.fixture
def client():
    os.environ['FLASK_ENV'] = 'testing'
    app.config['TESTING'] = True
    app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///:memory:'

    with app.app_context():
        db.create_all()

    with app.test_client() as client:
        yield client

    with app.app_context():
        db.drop_all()

def test_health_check(client):
    rv = client.get('/api/notifications/health')
    assert rv.status_code == 200
    assert rv.get_json() == {'service': 'notification-service', 'status': 'UP'}

def test_send_email_notification(client):
    payload = {
        'orderId': 101,
        'eventType': 'payment_success',
        'amount': 250.00
    }
    rv = client.post('/api/notifications/email', json=payload)
    assert rv.status_code == 201
    data = rv.get_json()
    assert data['channel'] == 'EMAIL'
    assert 'payment_success' in data['message']
    assert data['status'] == 'SENT'

def test_send_sms_notification(client):
    payload = {
        'eventType': 'payment_failed'
    }
    rv = client.post('/api/notifications/sms', json=payload)
    assert rv.status_code == 201
    data = rv.get_json()
    assert data['channel'] == 'SMS'

def test_invalid_channel(client):
    rv = client.post('/api/notifications/carrier_pigeon', json={})
    assert rv.status_code == 400
    assert 'Unknown channel' in rv.get_json()['error']
