# Makefile Nangor Blast
# Butuh JDK 21+ (javac & java). Tidak butuh Maven.
# Library Lanterna diunduh otomatis ke folder lib/ saat pertama kali build.
#
#   make          compile seluruh kode ke build/classes
#   make run      compile lalu jalankan game (tampilan terminal Lanterna)
#   make gui      compile lalu jalankan game dengan GUI Swing (bonus B01)
#   make run ARGS=--gui   sama dengan make gui; ARGS diteruskan ke program
#   make jar      bikin build/NangorBlast.jar
#   make clean    hapus folder build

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

# Pemisah classpath: ";" di Windows, ":" di Linux/macOS
ifeq ($(OS),Windows_NT)
  CPSEP := ;
else
  CPSEP := :
endif
RUN_CP := $(OUT)$(CPSEP)$(LANTERNA)

# wildcard rekursif (portable, tanpa `find`)
rwildcard = $(foreach d,$(wildcard $(1:=/*)),$(call rwildcard,$d,$2) $(filter $(subst *,%,$2),$d))
SOURCES := $(call rwildcard,$(SRC_DIR),*.java)

.PHONY: all build run gui jar clean deps

all: build

deps: $(LANTERNA)

$(LANTERNA):
	$(JAVA) scripts/FetchDeps.java $(LIB_DIR)

# Catatan: Makefile ini sengaja tidak memakai mkdir/rm supaya jalan di
# PowerShell/cmd maupun Git Bash. javac -d otomatis membuat folder output.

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
