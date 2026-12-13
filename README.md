\# Warehouse Inventory — Учёт складских товаров



Учебный проект для отработки Git workflow. Реализуется поэтапно:

Git → Linux → Docker → Docker Compose → Архитектура → Финальный проект.



\## Описание

Сервис для учёта товаров на складе: приход, расход, остатки, категории.



\## Функциональность (план)

\- Учёт товаров и их категорий

\- Операции прихода и расхода

\- Отчёты по остаткам

\- Отчёты по движению товаров





\## Часть 2. Docker-лабораторная (warehouse-simple)



REST API на Java 17 для учёта складских товаров, упакованное в Docker.



\### Endpoint'ы

\- `GET /products` — список товаров

\- `GET /health` — проверка работоспособности



\### Запуск

```powershell

cd warehouse-simple

javac App.java

java App

```



\### Docker

```powershell

docker build -t warehouse-api:latest .

docker run -d -p 8080:8080 --name warehouse-container warehouse-api:latest

```



\### Проверка

```powershell

curl.exe http://localhost:8080/products

docker ps

docker logs warehouse-container

```



\### Скриншоты

!\[API локально](warehouse-simple/screenshots/api-local.png)

!\[docker ps](warehouse-simple/screenshots/docker-ps.png)

