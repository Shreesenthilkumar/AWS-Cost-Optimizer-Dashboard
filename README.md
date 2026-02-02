AWS Cost Optimizer Dashboard

An end-to-end AWS Cost Optimizer Dashboard built using a Java-based serverless backend to analyze, store, and visualize AWS service-wise cost data.

 🚀 Features
- Fetches real AWS billing data using AWS Cost Explorer
- Java-based AWS Lambda backend (Java 17)
- Stores daily service-wise cost data in DynamoDB
- Detects abnormal cost spikes using comparison logic
- Fully automated daily execution using Amazon EventBridge
- Interactive cost visualization using Amazon QuickSight

🛠️ Tech Stack
- AWS Lambda (Java 17)
- AWS Cost Explorer
- Amazon DynamoDB
- Amazon EventBridge
- Amazon QuickSight
- AWS IAM
- Maven

 🧠 Architecture Overview
Cost Explorer → Lambda (Java) → DynamoDB → QuickSight  
(EventBridge triggers Lambda daily)

 📊 Dashboard Insights
- Daily AWS cost trend
- Top 5 cost-consuming AWS services
- Total AWS cost KPI
- Services requiring cost optimization attention

 📌 Learning Outcomes
- Hands-on experience with AWS billing and FinOps basics
- Serverless architecture using Java
- Cost monitoring and automation in cloud environments
- Data visualization using Amazon QuickSight


