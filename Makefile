.DEFAULT_GOAL := run
.PHONY: build run logs status stop studio

build:
	docker compose build

run:
	docker compose up --build -d

logs:
	docker compose logs -f

status:
	docker compose ps

stop:
	docker compose --profile tools down

studio:
	docker compose up -d studio
