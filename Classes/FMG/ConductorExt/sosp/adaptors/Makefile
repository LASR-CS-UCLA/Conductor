SUBDIRS = 

TARGETS = \
	SOSPAdaptor.class \
	SOSPCompress.class \
	SOSPDecompress.class \
	SOSPPower1.class \
	SOSPPower2.class \
	SOSPPower3.class \
	SOSPPower4.class \

.SUFFIXES: .java .class

local: $(TARGETS)

all: local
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
