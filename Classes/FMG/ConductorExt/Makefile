SUBDIRS = adaptors iface monitor planners sosp osdi

TARGETS = 

PROJECT_DIR=../../..

include $(PROJECT_DIR)/Classes/Makefile.in

all::
	@if [ -r "`echo $(CRYPTIX_PATH) | awk -F: '{print $$1}'`" ]; then \
	   cd security; \
	   make all; \
	fi

clean::
	@(cd security; make clean)
