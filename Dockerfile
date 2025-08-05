FROM openjdk:17-jdk-slim

# Установка Maven
RUN apt-get update && \
    apt-get install -y maven && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Создание директории для приложения
WORKDIR /app

# Копирование файлов проекта
COPY pom.xml .
COPY src ./src

# Сборка проекта
RUN mvn clean package -DskipTests

# Открытие порта
EXPOSE 8080

# Запуск приложения
CMD ["java", "-jar", "target/trading-ai-1.0.0.jar"]
