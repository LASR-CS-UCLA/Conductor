SUBDIRS = lib \
          bin \
          config \

TARGETS = JavaClasses

PROJECT_DIR = .

all:: local
	@(cd Classes; make all)

clean::
	@(cd Classes; make clean)

cleanlocal::
	rm -fr JavaClasses

include Makefile.in

JavaClasses:
	mkdir -p JavaClasses/FMG
	(cd JavaClasses/FMG ; ln -s ../../Classes Conductor)

installlocal:: all $(TARGETS)
	@echo ""
	@echo "Creating target directories ..."
	install -d $(BIN_INSTALL_DIR)
	install -d $(HOME_INSTALL_DIR)
	@echo ""
	@echo "Installing Conductor in $(BIN_INSTALL_DIR) ..."
	cat Conductor | \
	   sed 's%^INSTALL_DIR=$$%INSTALL_DIR=$(HOME_INSTALL_DIR)%' \
	                         > $(BIN_INSTALL_DIR)/Conductor
	chmod 755 $(BIN_INSTALL_DIR)/Conductor
	@echo ""
	@echo "Installing Conductor.properties.example in $(HOME_INSTALL_DIR) ..."
	install -m 644 Conductor.properties.example $(HOME_INSTALL_DIR)
	@echo ""
	@echo "Installing Conductor.jar in $(HOME_INSTALL_DIR)/lib ..."
	install -d $(HOME_INSTALL_DIR)/lib
	(cd JavaClasses ; jar -c0f $(HOME_INSTALL_DIR)/lib/Conductor.jar \
	       `find FMG/Conductor/ -name '*.class' -print`)

uninstall:
	rm -f $(BIN_INSTALL_DIR)/Conductor
	rm -fr $(HOME_INSTALL_DIR)
