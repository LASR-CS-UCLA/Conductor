#include <sys/time.h>
#include <unistd.h>

#define WARMUP_RUNS 5
#define TIMED_RUNS 1000

void doClientProt(int s, int argc, char *argv[]) {
   struct timeval start;
   struct timeval end;
   long rtt;
   int i;
   char c;
   char inc;
   double cumulative_rtt = 0;

   printf("Client protocol starting\n");

   c = 'a';
   for (i=0; i < WARMUP_RUNS + TIMED_RUNS; i++) {
      if (i == WARMUP_RUNS) {
         printf("================================================\n");
         printf("Warmup period ended\n");
         printf("================================================\n");
      }

      c = (c == 'z' ? 'a' : c+1);
      gettimeofday(&start, 0);
      write(s, &c, 1);
      read(s, &inc, 1);
      gettimeofday(&end, 0);
      if (inc!=c) {
         printf("ERROR: didn't get back what I sent!\n");
         exit(1);
      }

      rtt = ((end.tv_sec - start.tv_sec) * 1000000) + 
            end.tv_usec - start.tv_usec;

      printf("Start time was %ld %ld\n", start.tv_sec, start.tv_usec);
      printf("End time was %ld %ld\n", end.tv_sec, end.tv_usec);
      printf("Round trip time is %ld microseconds\n", rtt);

      if (i >= WARMUP_RUNS) {
         cumulative_rtt += rtt;
      }

      sleep(1);
   }

   printf("Average round trip time was %lf microseconds\n", 
          cumulative_rtt / TIMED_RUNS);

   close(s);
   exit(0);
}

void doServerProt(int s, int args, char *argv[]) {
   char c;

   printf("Server protocol starting\n");
   while (1) {
      if (read(s, &c, 1) <= 0) {
         printf("Server protocol ending(1)\n");
         close(s);
         exit(0);
      } else {
         if (write(s, &c, 1) <= 0) {
            printf("Server protocol ending(2)\n");
            close(s);
            exit(0);
         }
      }
   }
}
