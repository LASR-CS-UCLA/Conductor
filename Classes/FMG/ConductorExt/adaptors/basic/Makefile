SUBDIRS =

TARGETS = \
          NullAdaptor.class \
          Inc.class \
          Dec.class \
          BlockInc.class \
          BlockDec.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean
	@for dir in $(SUBDIRS); do \
	   (cd $$dir; make allclean) \
	done

.java.class:
	javac -g $<
