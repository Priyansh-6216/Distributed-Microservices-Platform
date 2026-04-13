import os
from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy
from flask_restful import Api, Resource
from datetime import datetime

app = Flask(__name__)
# Configurations
db_host = os.getenv('DB_HOST', 'localhost')
db_port = os.getenv('DB_PORT', '5432')
db_name = os.getenv('DB_NAME', 'notifications_db')
db_user = os.getenv('DB_USERNAME', 'postgres')
db_pass = os.getenv('DB_PASSWORD', 'postgres')

# For local testing, use SQLite, else postgres
if os.getenv('FLASK_ENV') == 'testing':
    app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///:memory:'
else:
    app.config['SQLALCHEMY_DATABASE_URI'] = f'postgresql://{db_user}:{db_pass}@{db_host}:{db_port}/{db_name}'

app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False

db = SQLAlchemy(app)
api = Api(app)

# --- Model ---
class Notification(db.Model):
    __tablename__ = 'notifications'
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, nullable=True) # Optional in some cases
    order_id = db.Column(db.Integer, nullable=True)
    channel = db.Column(db.String(50), nullable=False) # EMAIL, SMS, PUSH
    event_type = db.Column(db.String(50), nullable=False)
    message = db.Column(db.Text, nullable=False)
    status = db.Column(db.String(20), nullable=False, default='PENDING')
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

    def to_dict(self):
        return {
            'id': self.id,
            'user_id': self.user_id,
            'order_id': self.order_id,
            'channel': self.channel,
            'event_type': self.event_type,
            'message': self.message,
            'status': self.status,
            'created_at': self.created_at.isoformat()
        }

# --- Design Patterns: Template Method & Factory ---
class NotificationTemplate:
    def process_and_send(self, data):
        message = self.format_message(data)
        success = self.send(message, data)
        return message, success

    def format_message(self, data):
        raise NotImplementedError

    def send(self, message, data):
        raise NotImplementedError

class EmailNotification(NotificationTemplate):
    def format_message(self, data):
        event = data.get('eventType', 'update')
        amount = data.get('amount', 'N/A')
        return f"Event: {event}. Your payment of ${amount} was processed via Email."

    def send(self, message, data):
        print(f"Sending EMAIL: {message}")
        # Email sending logic using SMTP goes here
        return True

class SMSNotification(NotificationTemplate):
    def format_message(self, data):
        event = data.get('eventType', 'update')
        return f"SMS Alert: {event} processed successfully."

    def send(self, message, data):
        print(f"Sending SMS: {message}")
        # SMS sending logic using Twilio goes here
        return True

class NotificationFactory:
    @staticmethod
    def get_notifier(channel):
        if channel.upper() == 'EMAIL':
            return EmailNotification()
        elif channel.upper() == 'SMS':
            return SMSNotification()
        else:
            raise ValueError(f"Unknown channel: {channel}")

# --- REST Resources ---
class NotificationSender(Resource):
    def post(self, channel):
        data = request.get_json()
        if not data:
            return {'error': 'Invalid payload'}, 400

        try:
            notifier = NotificationFactory.get_notifier(channel)
            message, success = notifier.process_and_send(data)

            notif = Notification(
                order_id=data.get('orderId'),
                channel=channel.upper(),
                event_type=data.get('eventType', 'UNKNOWN'),
                message=message,
                status='SENT' if success else 'FAILED'
            )
            db.session.add(notif)
            db.session.commit()

            return notif.to_dict(), 201
        except ValueError as e:
            return {'error': str(e)}, 400
        except Exception as e:
            db.session.rollback()
            return {'error': str(e)}, 500

class NotificationDetail(Resource):
    def get(self, id):
        notif = Notification.query.get(id)
        if notif:
            return notif.to_dict(), 200
        return {'error': 'Not found'}, 404

class HealthCheck(Resource):
    def get(self):
        return {'service': 'notification-service', 'status': 'UP'}

# API Routes
api.add_resource(NotificationSender, '/api/notifications/<string:channel>')
api.add_resource(NotificationDetail, '/api/notifications/id/<int:id>')
api.add_resource(HealthCheck, '/api/notifications/health')

if __name__ == '__main__':
    with app.app_context():
        # Using simple context for direct script running, DB init recommended via migration tool
        pass
    app.run(host='0.0.0.0', port=5001, debug=True)
