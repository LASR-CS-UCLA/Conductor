SUBDIRS = comm messages

TARGETS = \
          AsyncEventException.class \
          StreamElem.class \
          Pointer.class \
          DataAccessPointer.class \
          BlockModPointer.class \
          Boundary.class \
          UpstreamBoundary.class \
          DownstreamBoundary.class \
          StreamAccessor.class \
          AdaptorWindow.class \
          Adaptor.class \
          IOManager.class \
          IAC.class \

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
