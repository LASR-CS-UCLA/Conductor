SUBDIRS = 

TARGETS = 

PROJECT_DIR = ..

include ../Makefile.in

installlocal::
	install -d $(HOME_INSTALL_DIR)/bin
	install -m 755 intercept $(HOME_INSTALL_DIR)/bin
	cat conductor | \
	   sed 's%^BIN_INSTALL_DIR=.*$$%BIN_INSTALL_DIR=$(BIN_INSTALL_DIR)%' |\
	   sed 's%^HOME_INSTALL_DIR=.*$$%HOME_INSTALL_DIR=$(HOME_INSTALL_DIR)%' |\
	   sed 's%^IPCEPT_MODULE=.*$$%IPCEPT_MODULE=$(IPCEPT_MODULE)%' \
	      > /etc/rc.d/init.d/conductor
	chmod 755 /etc/rc.d/init.d/conductor
