#include <sys/time.h>
#include <unistd.h>

#define BUFFER_SIZE 10240
#define BYTES_TO_PUMP (BUFFER_SIZE * 100000)

#define min(a,b) ((a) < (b) ? (a) : (b))

void doClientProt(int s) {
   char buf[BUFFER_SIZE];
   long bytesToGo = BYTES_TO_PUMP;

   write(s, buf, 1);
   while (bytesToGo > 0) {
      bytesToGo -= write(s, buf, min(BUFFER_SIZE, bytesToGo));
   }

   /* end handshake */
//   read(s, buf, 1);
}

void doServerProt(int s) {
   char buf[BUFFER_SIZE];
   long bytesToGo = BYTES_TO_PUMP;
   struct timeval start;
   struct timeval end;
   double totalTime;

   printf("Server protocol starting\n");

   read(s, buf, 1);
   gettimeofday(&start, 0);
   while (bytesToGo > 0) {
      bytesToGo -= read(s, buf, min(bytesToGo, BUFFER_SIZE));
   }
   gettimeofday(&end, 0);

   printf("Start time was %ld %ld\n", start.tv_sec, start.tv_usec);
   printf("End time was %ld %ld\n", end.tv_sec, end.tv_usec);
   totalTime = (double) (end.tv_sec - start.tv_sec) + 
                (((double) end.tv_usec - start.tv_usec) / 1000000);
   printf("Transported %ld bytes over %lf seconds", 
          (long) BYTES_TO_PUMP, totalTime);
   printf("Throughput was %lf Kbytes/sec\n", 
                               (BYTES_TO_PUMP / totalTime) / 1024);

   /* end handshake */
//   write(s, buf, 1);
}
