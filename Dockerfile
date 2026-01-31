# استخدام صورة Maven للبناء
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# نسخ ملفات المشروع
COPY pom.xml .
COPY src src

# بناء التطبيق
RUN mvn clean package -DskipTests

# استخدام صورة تشغيل خفيفة
FROM eclipse-temurin:17-jre

WORKDIR /app

# نسخ الـ JAR من مرحلة البناء
COPY --from=builder /app/target/todo_list-1.0.0.jar app.jar

# فتح منفذ التطبيق
EXPOSE 8080

# أمر تشغيل التطبيق
ENTRYPOINT ["java", "-jar", "app.jar"]