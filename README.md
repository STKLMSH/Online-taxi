## Онлайн такси

Веб-приложение «Онлайн-такси» отображает список водителей, их автомобили, тарифы, рейтинги и доступность. Можно найти водителя по имени или автомобилю через поиск, отфильтровать список по тарифу, посмотреть статистику поездок и скачать отчёт в CSV.

## Интерфейс

![Интерфейс веб-приложения Онлайн-такси 24/7](docs/main-menu.png)

## Структура проекта

```
Online-taxi/
├── Jenkinsfile
├── pom.xml
├── taxi-data/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/taxi/data/
│       │   └── resources/taxi.json
│       └── test/
│           ├── java/com/taxi/data/
│           └── resources/
├── taxi-core/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/taxi/core/
│       └── test/java/com/taxi/core/
└── taxi-web/
    ├── logging.properties
    ├── pom.xml
    └── src/main/
        ├── java/com/taxi/web/
        └── webapp/
            ├── css/
            ├── WEB-INF/
            └── index.jsp
```

## Запуск

JDK 21 и Maven 3.9 или новее

```bash
mvn clean install
cd taxi-web
mvn jetty:run
```

После запуска в странице браузера открыть [http://localhost:8080/taxi/](http://localhost:8080/taxi/)