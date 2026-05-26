from flask import Flask, request, jsonify
import numpy as np
from sklearn.linear_model import LinearRegression
from sklearn.preprocessing import PolynomialFeatures

app = Flask(__name__)

# ===== 模拟训练数据 =====
industries = ["IT", "金融", "教育", "医疗", "制造"]

# 每个行业的薪资数据: (工龄, 薪资)
training_data = {
    "IT":   [(1,6000),(2,8000),(3,11000),(4,14000),(5,17000),(6,20000),(7,22000),(8,25000),(10,30000),(12,34000),(15,40000)],
    "金融": [(1,7000),(2,9500),(3,13000),(4,16000),(5,19000),(6,22000),(7,25000),(8,28000),(10,33000),(12,37000),(15,42000)],
    "教育": [(1,4000),(2,5000),(3,6500),(4,8000),(5,9500),(6,11000),(7,12000),(8,13500),(10,16000),(12,18000),(15,21000)],
    "医疗": [(1,5000),(2,7000),(3,9000),(4,11000),(5,13000),(6,15000),(7,17000),(8,19000),(10,23000),(12,26000),(15,30000)],
    "制造": [(1,4500),(2,5500),(3,7000),(4,8500),(5,10000),(6,11500),(7,13000),(8,14000),(10,16500),(12,18500),(15,21000)],
}

industry_to_id = {name: i for i, name in enumerate(industries)}

# ===== 训练线性回归模型 (全行业) =====
all_x = []
all_y = []
for pairs in training_data.values():
    for age, salary in pairs:
        all_x.append([age])
        all_y.append(salary)

linear_model = LinearRegression()
linear_model.fit(np.array(all_x), np.array(all_y))

# ===== 训练多项式回归模型 (分行业) =====
poly_x = []
poly_y = []
for name, pairs in training_data.items():
    for age, salary in pairs:
        poly_x.append([industry_to_id[name], age])
        poly_y.append(salary)

poly = PolynomialFeatures(degree=2, include_bias=False)
poly_x_poly = poly.fit_transform(np.array(poly_x))
poly_model = LinearRegression()
poly_model.fit(poly_x_poly, np.array(poly_y))


# ===== API 1: 线性回归预测 =====
@app.route("/SalaryLinearRegressionPredict", methods=["POST"])
def salary_linear_predict():
    data = request.get_json()
    working_age = float(data["workingAge"])
    result = linear_model.predict([[working_age]])[0]
    return jsonify({"result": float(result)})


# ===== API 2: 多项式回归预测 (分行业) =====
@app.route("/SalaryPolynomialFeaturesPredict", methods=["POST"])
def salary_poly_predict():
    data = request.get_json()
    industry_type = data["industryType"]
    working_age = float(data["workingAge"])
    industry_id = industry_to_id.get(industry_type, 0)
    x = poly.transform(np.array([[industry_id, working_age]]))
    result = poly_model.predict(x)[0]
    return jsonify({"result": float(result)})


# ===== API 3: limitTest =====
@app.route("/limitTest/<int:type>", methods=["GET"])
def limit_test(type):
    return jsonify({"result": type * 10})


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=True)
