SUBDIRS = templates

PROJECT_DIR = ..

include ../Makefile.in

installlocal::
	install -d $(HOME_INSTALL_DIR)/config
	install NodeInfo.example.StaticPlanner $(HOME_INSTALL_DIR)/config
	install NodeInfo.example.TemplatePlanner $(HOME_INSTALL_DIR)/config
	install security.cfg.example $(HOME_INSTALL_DIR)/config
	@# add a workable default configuration for edge nodes
	@if [ ! -f $(HOME_INSTALL_DIR)/config/ConductorNet ]; then \
	   echo -n "Installing a default ConductorNet file in "; \
           echo    "$(HOME_INSTALL_DIR)/config"; \
	   echo "0.0.0.0/0" > $(HOME_INSTALL_DIR)/config/ConductorNet; \
	fi
