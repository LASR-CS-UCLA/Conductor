SUBDIRS = Classes \
          lib \
          bin \
          Documentation/Classes \

INSTALL_ONLY_SUBDIRS = config

TARGETS = ./.java_version

PROJECT_DIR = .

include Makefile.in

extensions:
	@(cd Classes && make extensions)

installlocal:: $(TARGETS) $(PROJECT_DIR)/java_home
	@echo ""
	@echo "Creating target directories ..."
	install -d $(BIN_INSTALL_DIR)
	install -d $(HOME_INSTALL_DIR)
	@echo ""
	@echo "Installing Conductor in $(HOME_INSTALL_DIR)/bin ..."
	install -d $(HOME_INSTALL_DIR)/bin
	cat Conductor |                                               \
	   sed 's%^INSTALL_DIR=$$%INSTALL_DIR=$(HOME_INSTALL_DIR)%' | \
	   sed 's%^IPCEPT_PATH=.*$$%IPCEPT_PATH=$(IPCEPT_PATH)%' |    \
	   sed 's%^IPCEPT_LIB=.*$$%IPCEPT_LIB=$(IPCEPT_LIB)%' |       \
	   sed 's%^CRYPTIX_PATH=.*$$%CRYPTIX_PATH=$(CRYPTIX_PATH)%' | \
	   sed 's%^PERL=.*$$%PERL=$(PERL)%'   \
	                         > $(HOME_INSTALL_DIR)/bin/Conductor
	chmod 755 $(HOME_INSTALL_DIR)/bin/Conductor
	@echo ""
	@echo "Creating symlink $(BIN_INSTALL_DIR)/Conductor ..."
	ln -sf $(HOME_INSTALL_DIR)/bin/Conductor $(BIN_INSTALL_DIR)/Conductor
	@echo ""
	@echo "Creating symlink for the selected version of java ..."
	@# Dont' use "ln -sf" or the link target will get touched (why?)
	rm -f $(HOME_INSTALL_DIR)/java_home
	ln -s `$(PERL) -e 'print readlink("java_home")'` \
	                          $(HOME_INSTALL_DIR)/java_home
	@echo ""
	@echo  -n "Installing Conductor.properties.example in "
	@echo     "$(HOME_INSTALL_DIR) ..."
	install -m 644 Conductor.properties.example $(HOME_INSTALL_DIR)
	@if [ ! -e $(HOME_INSTALL_DIR)/Conductor.properties ]; then    \
	   echo  -n "Installing a default Conductor.properties in ";   \
	   echo     "$(HOME_INSTALL_DIR) ...";                         \
	   echo -n "install -m 644 Conductor.properties.example ";     \
	   echo    "$(HOME_INSTALL_DIR)/Conductor.properties";         \
	   install -m 644 Conductor.properties.example                 \
	                  $(HOME_INSTALL_DIR)/Conductor.properties;    \
	fi


uninstall:
	rm -f $(BIN_INSTALL_DIR)/Conductor
	rm -fr $(HOME_INSTALL_DIR)
	rm -f $(RC_INSTALL_DIR)/conductor

immaculate: clean
	rm -f ./javac
	rm -f ./java_home

restart:
	@if [ "`whoami`" = "root" ]; then            \
	   $(RC_INSTALL_DIR)/conductor restart;      \
	else                                         \
	   sudo $(RC_INSTALL_DIR)/conductor restart; \
	fi
