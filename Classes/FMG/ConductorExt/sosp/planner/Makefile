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
          VectorOfStacks.class \
	  Compressor1.class \
	  Encryptor1.class \
	  Scheduler1.class \
	  Un_Compressor1.class \
	  Un_Encryptor1.class \
	  Un_Scheduler1.class \
	  Trigger_Scheduler1.class \
	  Extension_Scheduler1.class


.SUFFIXES: .java .class

local: $(TARGETS)

all: local

clean:
	rm -f $(TARGETS)

allclean: clean

.java.class:
	javac -g $<
