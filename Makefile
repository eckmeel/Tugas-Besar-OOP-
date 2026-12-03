
JAVAC  ?= javac
JAVA   ?= java
JAR    ?= jar
JFLAGS := --release 21 -encoding UTF-8 -Xlint:all,-this-escape

SRC_DIR  := src/main/java
BUILD    := build
OUT      := $(BUILD)/classes
MAIN     := nangorblast.Main
JARFILE  := $(BUILD)/NangorBlast.jar

LIB_DIR  := lib
LANTERNA := $(LIB_DIR)/lanterna-3.1.3.jar

ifeq ($(OS),Windows_NT)
  CPSEP := ;
else
  CPSEP := :
endif
RUN_CP := $(OUT)$(CPSEP)$(LANTERNA)

rwildcard = $(foreach d,$(wildcard $(1:=/*)),$(call rwildcard,$d,$2) $(filter $(subst *,%,$2),$d))
SOURCES := $(call rwildcard,$(SRC_DIR),*.java)

.PHONY: all build run gui jar clean deps

all: build

deps: $(LANTERNA)

$(LANTERNA):
	$(JAVA) scripts/FetchDeps.java $(LIB_DIR)

build: $(SOURCES) $(LANTERNA)
	$(JAVAC) $(JFLAGS) -cp $(LANTERNA) -d $(OUT) $(SOURCES)

run: build
	$(JAVA) -cp "$(RUN_CP)" $(MAIN) $(ARGS)

gui: build
	$(JAVA) -cp "$(RUN_CP)" $(MAIN) --gui

jar: build
	$(JAR) --create --file $(JARFILE) --main-class $(MAIN) --manifest scripts/manifest.txt -C $(OUT) .

clean:
	$(JAVA) scripts/Clean.java $(BUILD)
