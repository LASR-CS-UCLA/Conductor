SUBDIRS = templates

PROJECT_DIR = ..

include ../Makefile.in

installlocal::
	install -d $(HOME_INSTALL_DIR)/config
	install UserPrefs.example.StaticPlanner $(HOME_INSTALL_DIR)/config
	install NodeInfo.example.TemplatePlanner $(HOME_INSTALL_DIR)/config
	install UserPrefs.example.TemplatePlanner $(HOME_INSTALL_DIR)/config
	install LinkInfo.example.TemplatePlanner $(HOME_INSTALL_DIR)/config
	install LinkInfo.modem.example.TemplatePlanner \
	        $(HOME_INSTALL_DIR)/config
	install LinkInfo.lan.example.TemplatePlanner $(HOME_INSTALL_DIR)/config
	install security.cfg.example $(HOME_INSTALL_DIR)/config
	@# add a workable default configuration for edge nodes
	@if [ ! -f $(HOME_INSTALL_DIR)/config/ConductorNet ]; then \
	   echo -n "Installing a default ConductorNet file in "; \
           echo    "$(HOME_INSTALL_DIR)/config"; \
	   echo "0.0.0.0/0" > $(HOME_INSTALL_DIR)/config/ConductorNet; \
	fi
	@# add workable command line options
	@if [ ! -f $(HOME_INSTALL_DIR)/config/command_line_options ]; then \
	   echo -n "Installing a default command_line_options file in "; \
           echo    "$(HOME_INSTALL_DIR)/config"; \
	   echo "-vv -E" > $(HOME_INSTALL_DIR)/config/command_line_options; \
	fi
