TARGETS = DataFlowMessage.class \
          DataFlowInit.class \
          RawData.class \
          DataFlowClose.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
