# ARA 344 — Geometria Algébrica em Scala
SCALAC ?= scalac
JAVA ?= java
ifdef SCALA_HOME
SCALAC := $(SCALA_HOME)/bin/scalac
SCALA_LIB ?= $(SCALA_HOME)/lib
endif
SCALA_LIB ?= $(dir $(shell command -v $(SCALAC)))../lib
FONTES := $(wildcard src/ara344/*.scala)

.PHONY: build test demo serve clean

build:
	mkdir -p build/classes
	$(SCALAC) -encoding UTF-8 -d build/classes $(FONTES)

test: build
	mkdir -p build/test-classes
	$(SCALAC) -encoding UTF-8 -cp build/classes -d build/test-classes tests/TestAra344.scala
	$(JAVA) -Dfile.encoding=UTF-8 -cp "build/classes:build/test-classes:$(SCALA_LIB)/*" ara344test.TestAra344

demo:
	./bin/ara344 demo

serve:
	./bin/ara344 serve

clean:
	rm -rf build
