SUBDIRS = adaptors iface monitor security sosp

TARGETS = 

.SUFFIXES: .java .class

all: $(TARGETS)
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make all) \
	done

clean:
	rm -f $(TARGETS)

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
	done

.java.class:
	javac -g $<
