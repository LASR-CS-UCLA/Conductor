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
	@echo "Installing version file in $(HOME_INSTALL_DIR) ..."
	@(VFILE=$(HOME_INSTALL_DIR)/version;                              \
	 cond_files=`find FMG/Conductor -name '*.java' -print`;           \
	 cond=`ls -alt --full-time $$cond_files |                         \
	       head -1 | awk '{printf("%s %s %s %s",$$7,$$8,$$9,$$10)}'`; \
	 echo "Conductor classes updated: $$cond" > $$VFILE;              \
	 ext_files=`find FMG/ConductorExt -name '*.java' -print`;         \
	 ext=`ls -alt --full-time $$ext_files |                           \
	      head -1 | awk '{printf("%s %s %s %s",$$7,$$8,$$9,$$10)}'`;  \
	 echo "Extension classes updated: $$ext" >> $$VFILE )
