# FMG is only a subdir for all and clean, so do it below
SUBDIRS = 

BUILD_ONLY_SUBDIRS = FMG

CLEAN_ONLY_SUBDIRS = FMG

TARGETS = 

PROJECT_DIR = ..

include $(PROJECT_DIR)/Classes/Makefile.in

extensions:
	@(cd FMG/ConductorExt && make all)

installlocal:: all $(PROJECT_DIR)/java_home
	@echo "Installing Conductor.jar in $(HOME_INSTALL_DIR)/lib ..."
	install -d $(HOME_INSTALL_DIR)/lib
	($(PROJECT_DIR)/java_home/bin/jar -c0f        \
	        $(HOME_INSTALL_DIR)/lib/Conductor.jar \
		`find FMG/Conductor/ FMG/ConductorExt/ -name '*.class' -print`)
