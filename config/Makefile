SUBDIRS = templates

PROJECT_DIR = ..

include ../Makefile.in

installlocal::
	install -d $(HOME_INSTALL_DIR)/config
	install NodeInfo.example.StaticPlanner $(HOME_INSTALL_DIR)/config
	install NodeInfo.example.TemplatePlanner $(HOME_INSTALL_DIR)/config
	install security.cfg.example $(HOME_INSTALL_DIR)/config
