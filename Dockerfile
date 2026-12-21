# Etapa 1: compila o projeto e gera o .jar
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copia primeiro só o que define as dependências, para o Docker reaproveitar o cache
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

# Agora copia o código e gera o .jar (os testes rodam no CI, não aqui)
COPY src src
RUN ./mvnw -B package -DskipTests

# Etapa 2: imagem final, só com o Java para rodar
FROM eclipse-temurin:21-jre
WORKDIR /app

# Roda sem ser root, uma boa prática de segurança
RUN useradd --system app
USER app

COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]