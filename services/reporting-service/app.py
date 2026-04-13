import os
import requests
from flask import Flask, jsonify, request
from flask_restful import Api, Resource
from flask_sqlalchemy import SQLAlchemy

app = Flask(__name__)

# Configurations
db_host = os.getenv('DB_HOST', 'localhost')
db_port = os.getenv('DB_PORT', '5432')
db_name = os.getenv('DB_NAME', 'reports_db')
db_user = os.getenv('DB_USERNAME', 'postgres')
db_pass = os.getenv('DB_PASSWORD', 'postgres')

if os.getenv('FLASK_ENV') == 'testing':
    app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///:memory:'
else:
    app.config['SQLALCHEMY_DATABASE_URI'] = f'postgresql://{db_user}:{db_pass}@{db_host}:{db_port}/{db_name}'

app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False

db = SQLAlchemy(app)
api = Api(app)

USER_SERVICE_URL = os.getenv('USER_SERVICE_URL', 'http://localhost:8081')
ORDER_SERVICE_URL = os.getenv('ORDER_SERVICE_URL', 'http://localhost:8082')
PAYMENT_SERVICE_URL = os.getenv('PAYMENT_SERVICE_URL', 'http://localhost:8083')

# --- Design Patterns: Facade ---
class ReportingFacade:
    """
    Facade Pattern to aggregate data from multiple diverse microservices.
    """
    @staticmethod
    def get_dashboard_summary():
        data = {}
        try:
            users_res = requests.get(f"{USER_SERVICE_URL}/api/users", timeout=2)
            data['total_users'] = len(users_res.json()) if users_res.status_code == 200 else "Unavailable"
        except Exception:
            data['total_users'] = "Error connecting"

        try:
            orders_res = requests.get(f"{ORDER_SERVICE_URL}/api/orders", timeout=2)
            data['total_orders'] = len(orders_res.json()) if orders_res.status_code == 200 else "Unavailable"
        except Exception:
            data['total_orders'] = "Error connecting"
            
        # Add simpler or mock payment info for dashboard
        data['system_status'] = 'Operational'
        
        return data

# --- Design Patterns: Strategy ---

class ReportStrategy:
    def format_report(self, raw_data):
        raise NotImplementedError

class JSONReportStrategy(ReportStrategy):
    def format_report(self, raw_data):
        return raw_data  # JSON is handled by Flask's jsonify

class CSVReportStrategy(ReportStrategy):
    def format_report(self, raw_data):
        # A mock implementation returning CSV string
        if not raw_data: return ""
        lines = []
        if type(raw_data) is dict:
            lines.append(",".join(raw_data.keys()))
            lines.append(",".join([str(v) for v in raw_data.values()]))
        return "\n".join(lines)


# --- REST Resources ---

class DashboardResource(Resource):
    def get(self):
        summary = ReportingFacade.get_dashboard_summary()
        return jsonify(summary)

class OrderReportResource(Resource):
    def get(self):
        format_type = request.args.get('format', 'json').lower()
        try:
            res = requests.get(f"{ORDER_SERVICE_URL}/api/orders", timeout=3)
            raw_data = res.json() if res.status_code == 200 else []
        except Exception as e:
            raw_data = {"error": str(e)}

        strategy = JSONReportStrategy()
        if format_type == 'csv':
            strategy = CSVReportStrategy()
            return app.response_class(
                response=strategy.format_report(raw_data),
                status=200,
                mimetype='text/csv'
            )
        else:
            return jsonify(strategy.format_report(raw_data))

class HealthCheck(Resource):
    def get(self):
        return {'service': 'reporting-service', 'status': 'UP'}

# API Routes
api.add_resource(DashboardResource, '/api/reports/dashboard')
api.add_resource(OrderReportResource, '/api/reports/orders')
api.add_resource(HealthCheck, '/api/reports/health')

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    app.run(host='0.0.0.0', port=5002, debug=True)
