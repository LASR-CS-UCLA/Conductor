SUBDIRS = 

TARGETS = 

PROJECT_DIR = ..

include ../Makefile.in

installlocal::
	install -d $(HOME_INSTALL_DIR)/bin
	install -m 755 intercept $(HOME_INSTALL_DIR)/bin
	install -m 755 cleanup_attachments $(HOME_INSTALL_DIR)/bin
	cat conductor | \
	   sed 's%^BIN_INSTALL_DIR=.*$$%BIN_INSTALL_DIR=$(BIN_INSTALL_DIR)%' |\
	   sed 's%^HOME_INSTALL_DIR=.*$$%HOME_INSTALL_DIR=$(HOME_INSTALL_DIR)%' |\
	   sed 's%^IPCEPT_MODULE=.*$$%IPCEPT_MODULE=$(IPCEPT_MODULE)%' \
	      > $(RC_INSTALL_DIR)/conductor
	chmod 755 $(RC_INSTALL_DIR)/conductor
