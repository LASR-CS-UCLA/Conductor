#include <sys/time.h>
#include <unistd.h>
#include <stdio.h>
#include <string.h>
#include <signal.h>

#define MAX_COMMAND_LINE_LEN 100

int getarg(char *cmd) {
   int i;
   while (*cmd != '\0') {
      if (*cmd == ' ') {
         return atoi(cmd + 1);
      }
      cmd++;
   }
   return 0;
}

int handleCommand(int s, char *cmd) {
   if (strcmp(cmd, "quit") == 0) {
      return 0;  // stop waiting for commands
   }

   if (cmd[0] == 'w') {
      int i;
      char c = 'x';
      int num = getarg(cmd);
      printf("Writing %d bytes ... ", num);
      fflush(stdout);

      for (i=0; i<num; i++) {
         if (write(s, &c, 1) <= 0) {
            perror("write");
            break;
         }
      }

      printf("Wrote %d bytes\n", i);
   } else if (cmd[0] == 'r') {
      int i;
      char c;
      int num = getarg(cmd);
      printf("Reading %d bytes ... ", num);
      fflush(stdout);

      for (i=0; i<num; i++) {
         int res = read(s, &c, 1);
         if (res == 0) {
            printf("EOF ... ");
            break;
         } else if (res < 0) {
            perror("read");
            break;
         } else {
         }
      }

      printf("Read %d bytes\n", i);
   } else if (cmd[0] == 'c') {
      if (cmd[1] == 'i') {
         shutdown(s, 0);
         printf("Input closed\n");
      } else if (cmd[1] == 'o') {
         shutdown(s, 1);
         printf("Output closed\n");
      } else {
         close(s);
         printf("Socket closed\n");
      }
   } else {
      printf("Available commands: \n");
      printf("    quit    - exit program\n");
      printf("    ci      - close input\n");
      printf("    co      - close output\n");
      printf("    c       - close socket\n");
      printf("    w <num> - write num bytes to remote\n");
      printf("    r <num> - read num bytes from remote\n");
   }

   return 1;  // wait for next command
}

void getCommand(char *cmd) {
   int i;
   cmd[0]='\0';

   while (strlen(cmd) == 0) {
      printf("? ");
      fflush(stdout);
   
      fgets(cmd, MAX_COMMAND_LINE_LEN, stdin);

      for (i=0; i < MAX_COMMAND_LINE_LEN; i++) {
         if (cmd[i] == '\n') {
            cmd[i]='\0';
            break;
         }
      }
   }
}

void doClientProt(int s, int argc, char *argv[]) {
   char cmd[MAX_COMMAND_LINE_LEN];

   signal(SIGPIPE, SIG_IGN);

   for (getCommand(cmd); handleCommand(s, cmd); getCommand(cmd));
   exit(0);
}

void doServerProt(int s, int args, char *argv[]) {
   char cmd[MAX_COMMAND_LINE_LEN];

   signal(SIGPIPE, SIG_IGN);

   for (getCommand(cmd); handleCommand(s, cmd); getCommand(cmd));
   exit(0);
}
