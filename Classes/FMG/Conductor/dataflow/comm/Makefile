TARGETS = DataFlowInputStream.class \
          DataFlowOutputStream.class \
          RawDataInputStream.class \
          RawDataOutputStream.class \
          DataFlowReader.class \
          DataFlowWriter.class \
          DataConnectionAcceptor.class \
          DataConnectionMaker.class \
          Interceptor.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
