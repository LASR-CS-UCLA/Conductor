SUBDIRS = lib \
          Classes \
          bin \
          Documentation/Classes \

INSTALL_ONLY_SUBDIRS = config

TARGETS = ./.java_version

PROJECT_DIR = .

include Makefile.in

extensions:
	@(cd Classes/FMG/ConductorExt ; make all)

installlocal:: all $(TARGETS)
	@echo ""
	@echo "Creating target directories ..."
	install -d $(BIN_INSTALL_DIR)
	install -d $(HOME_INSTALL_DIR)
	@echo ""
	@echo "Installing Conductor in $(HOME_INSTALL_DIR)/bin ..."
	install -d $(HOME_INSTALL_DIR)/bin
	cat Conductor | \
	   sed 's%^INSTALL_DIR=$$%INSTALL_DIR=$(HOME_INSTALL_DIR)%' | \
	   sed 's%^JAVA_HOME=.*$$%JAVA_HOME=$(JAVA_HOME)%' | \
	   sed 's%^IPCEPT_PATH=.*$$%IPCEPT_PATH=$(IPCEPT_PATH)%' | \
	   sed 's%^IPCEPT_LIB=.*$$%IPCEPT_LIB=$(IPCEPT_LIB)%' | \
	   sed 's%^CRYPTIX_PATH=.*$$%CRYPTIX_PATH=$(CRYPTIX_PATH)%' \
	                         > $(HOME_INSTALL_DIR)/bin/Conductor
	chmod 755 $(HOME_INSTALL_DIR)/bin/Conductor
	@echo ""
	@echo "Creating symlink $(BIN_INSTALL_DIR)/Conductor ..."
	ln -sf $(HOME_INSTALL_DIR)/bin/Conductor $(BIN_INSTALL_DIR)/Conductor
	@echo ""
	@echo  -n "Installing Conductor.properties.example in "
	@echo     "$(HOME_INSTALL_DIR) ..."
	install -m 644 Conductor.properties.example $(HOME_INSTALL_DIR)
	if [ ! -e $(HOME_INSTALL_DIR)/Conductor.properties ]; then \
	   install -m 644 Conductor.properties.example \
	                  $(HOME_INSTALL_DIR)/Conductor.properties; \
	fi


uninstall:
	rm -f $(BIN_INSTALL_DIR)/Conductor
	rm -fr $(HOME_INSTALL_DIR)
