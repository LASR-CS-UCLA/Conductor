TARGETS = DataFlowInputStream.class \
          DataFlowOutputStream.class \
          RawDataInputStream.class \
          RawDataOutputStream.class \
          InputJob.class \
          OutputJob.class \
          IO.class \
          RawIO.class \
          ConductorIO.class \
          Interceptor.class \
          ConductorServer.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
