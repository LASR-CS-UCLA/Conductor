TARGETS = DataCommIn.class \
          DataCommOut.class \
          DataCommServer.class \
          RawDataCommIn.class \
          RawDataCommOut.class \

.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
