############
# Config is not listed in SUBDIRS because we only want to do all and 
# clean, not install.  Entries to explicitly make all and clean for 
# Config are below.
############
SUBDIRS = lib \
          bin \
          config \
          Documentation/Classes \

TARGETS = 

PROJECT_DIR = .

all:: local
	@(cd Classes; make all)

cleanlocal:: cleanJavaClasses

clean::
	@(cd Classes; make clean)

include Makefile.in

installlocal:: all $(TARGETS)
	@echo ""
	@echo "Creating target directories ..."
	install -d $(BIN_INSTALL_DIR)
	install -d $(HOME_INSTALL_DIR)
	@echo ""
	@echo "Installing Conductor in $(HOME_INSTALL_DIR)/bin ..."
	install -d $(HOME_INSTALL_DIR)/bin
	cat Conductor | \
	   sed 's%^INSTALL_DIR=$$%INSTALL_DIR=$(HOME_INSTALL_DIR)%' \
	                         > $(HOME_INSTALL_DIR)/bin/Conductor
	chmod 755 $(HOME_INSTALL_DIR)/bin/Conductor
	@echo ""
	@echo "Creating symlink $(BIN_INSTALL_DIR)/Conductor ..."
	rm -f $(BIN_INSTALL_DIR)/Conductor
	ln -s $(HOME_INSTALL_DIR)/bin/Conductor $(BIN_INSTALL_DIR)/Conductor
	@echo ""
	@echo  -n "Installing Conductor.properties.example in "
	@echo     "$(HOME_INSTALL_DIR) ..."
	install -m 644 Conductor.properties.example $(HOME_INSTALL_DIR)
	@echo ""
	@echo "Installing Conductor.jar in $(HOME_INSTALL_DIR)/lib ..."
	install -d $(HOME_INSTALL_DIR)/lib
	(cd JavaClasses ; jar -c0f $(HOME_INSTALL_DIR)/lib/Conductor.jar \
	       `find FMG/Conductor/ -name '*.class' -print`)

uninstall:
	rm -f $(BIN_INSTALL_DIR)/Conductor
	rm -fr $(HOME_INSTALL_DIR)
