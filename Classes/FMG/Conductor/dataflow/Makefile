SUBDIRS = comm messages adaptors

TARGETS = \
          AsyncEventException.class \
          StreamElem.class \
          Endpoint.class \
          Pointer.class \
          DataAccessPointer.class \
          BlockModPointer.class \
          WindowBoundary.class \
          AdaptorWindow.class \
          Adaptor.class \
          IOManager.class \
          IAC.class \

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
