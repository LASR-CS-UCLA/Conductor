TARGETS = Adaptation.class \
	  AdaptationEntity.class \
          AdaptationVector.class \
          AdapterDB.class \
          AdapterEntityStack.class \
          Compress.class \
          Encrypt.class \
          EnvMonitorExt.class \
          Exeplan1.class \
          Group.class \
          GroupVector.class \
          PLAN.class \
          PlanInfo.class \
          Planning.class \
          ProblemVector.class \
          ProblemVectorNode.class \
          ResourceNode.class \
          Rule.class \
          RulesAssociation.class \
          RulesOrder.class \
          Schedule.class \
          SetOfAdaptations.class \
          VectorAdaptationStack.class \
          VectorOfStacks.class


.SUFFIXES: .java .class

all: $(TARGETS)

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
