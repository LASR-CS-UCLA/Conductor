TARGETS = \
          RawDataInputStream.class \
          RawDataOutputStream.class \
          DataFlowInputStream.class \
          DataFlowOutputStream.class \
          IO.class \
          ConductorIO.class \
          RawIO.class \
          InputJob.class \
          OutputJob.class \
          Interceptor.class \
          ConductorServer.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
