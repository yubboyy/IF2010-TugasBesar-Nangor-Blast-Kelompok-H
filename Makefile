# Jalan di sh maupun cmd: di Windows, mingw32-make tidak mengenal ./gradlew, jadi wrapper dipanggil lewat java.

JAVA    := $(if $(JAVA_HOME),"$(JAVA_HOME)/bin/java",java)
GRADLEW := $(JAVA) -jar gradle/wrapper/gradle-wrapper.jar
JAR     := build/libs/nangor-blast.jar

.PHONY: all compile build run run-gui test clean

all: build

## compile: kompilasi source Java saja
compile:
	$(GRADLEW) compileJava

## build: kompilasi + bungkus menjadi jar yang bisa dijalankan
build:
	$(GRADLEW) jar

## run: build lalu jalankan game
run: build
	$(JAVA) -jar $(JAR)

## run-gui: build lalu jalankan game di jendela GUI (bonus B01)
run-gui: build
	$(JAVA) -jar $(JAR) --gui

## test: jalankan unit test
test:
	$(GRADLEW) test

## clean: hapus hasil build dan log
clean:
	$(GRADLEW) clean
