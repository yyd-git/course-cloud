#!/bin/bash

echo "======================================"
echo "1. 尝试在没有 Token 的情况下访问学生列表（应失败）"
echo "======================================"

curl -i -X GET "http://localhost:8090/api/user/students"
echo -e "\n\n"


echo "======================================"
echo "2. 登录获取 JWT Token"
echo "======================================"

LOGIN_RESPONSE=$(curl -s -X POST "http://localhost:8081/api/user/login" \
  -H "Content-Type: application/json" \
  -d '{
        "username": "yyd",
        "password": "123456"
      }')

echo "登录返回：$LOGIN_RESPONSE"
echo


# 正确从 data.token 获取
TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.data.token')

if [ "$TOKEN" = "null" ] || [ -z "$TOKEN" ]; then
    echo "❌ 未能正确获取 token，请检查登录接口！"
    exit 1
fi

echo "成功获取 Token：$TOKEN"
echo


echo "======================================"
echo "3. 使用 Token 再次访问学生列表（应成功）"
echo "======================================"

curl -i -X GET "http://localhost:8090/api/user/students" \
  -H "Authorization: Bearer $TOKEN"

echo -e "\n\n"