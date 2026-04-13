import pytest
import os
from app import app, db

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
    rv = client.get('/api/reports/health')
    assert rv.status_code == 200
    assert rv.get_json() == {'service': 'reporting-service', 'status': 'UP'}

# In a real test suite, you'd mock requests.get here to accurately test the facade
