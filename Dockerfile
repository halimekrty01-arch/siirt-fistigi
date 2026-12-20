# Bulutta (ör. Render, Railway, Fly.io) çalıştırmak için kap tanımı (K53).
# Yerel paketle aynı jar'ı üretir: arayüz jar'ın içinde, tek adres.
# Bu bilgisayarda Docker yok; dosya burada denenmedi — DOĞRULANMALI.
#
#   docker build -t siirtfistik .
#   docker run -p 8080:8080 siirtfistik      → http://localhost:8080

# 1) Arayüz (React) derlenir. Belgeler ekranı docs/*.md'yi derlemede okur (K25, K42).
FROM node:26-alpine AS arayuz
WORKDIR /kaynak
COPY docs ./docs
COPY arayuz/package.json arayuz/package-lock.json ./arayuz/
RUN npm --prefix arayuz ci --no-fund --no-audit
COPY arayuz ./arayuz
RUN npm --prefix arayuz run build

# 2) Java modülleri derlenir; api/pom.xml arayuz/dist'i jar'a static/ olarak koyar.
FROM eclipse-temurin:21-jdk AS java
WORKDIR /kaynak
COPY . .
COPY --from=arayuz /kaynak/arayuz/dist ./arayuz/dist
RUN chmod +x mvnw && ./mvnw -B -q install -DskipTests

# 3) Yalnızca çalıştırma: küçük JRE + tek jar.
FROM eclipse-temurin:21-jre
WORKDIR /uygulama
COPY --from=java /kaynak/api/target/siirtfistik-api-0.1.0-SNAPSHOT.jar ./siirtfistik.jar
# Veritabanı /veri altında; kalıcı disk bağlanmazsa yeniden başlatmada silinir
# ve uygulama TASLAK VERİ ile açılır (K43, K50).
ENV SIIRTFISTIK_VERITABANI=/veri/siirtfistik.db
RUN mkdir -p /veri
EXPOSE 8080
# Bulut sağlayıcıları portu PORT ortam değişkeniyle verir.
CMD ["sh", "-c", "exec java -Dserver.port=${PORT:-8080} -jar siirtfistik.jar"]
