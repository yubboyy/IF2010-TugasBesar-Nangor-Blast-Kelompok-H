# Windows: jalankan dari Git Bash, atau pakai gradlew.bat langsung.

GRADLEW := ./gradlew
JAR     := build/libs/nangor-blast.jar

.PHONY: all compile build run test clean

all: build

## compile: kompilasi source Java saja
compile:
	$(GRADLEW) compileJava

## build: kompilasi + bungkus menjadi jar yang bisa dijalankan
build:
	$(GRADLEW) jar

## run: build lalu jalankan game
run: build
	java -jar $(JAR)

## test: jalankan unit test
test:
	$(GRADLEW) test

## clean: hapus hasil build dan log
clean:
	$(GRADLEW) clean
	rm -rf logs
