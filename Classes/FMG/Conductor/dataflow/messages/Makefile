TARGETS = DataFlowMessage.class \
          DataFlowInit.class \
          RawData.class \
          DataFlowMessageFactory.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

.java.class:
	javac -g $<
