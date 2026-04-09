// pthreads_benchmark.c
#include <stdio.h>
#include <stdlib.h>
#include <pthread.h>
#include <math.h>
#include <time.h>
#include <sys/time.h>


typedef struct {
    int thread_id;
    long iterations;
    volatile double *result; 
} thread_args_t;

pthread_mutex_t print_mutex = PTHREAD_MUTEX_INITIALIZER;

void *heavy_task(void *arg) {
    thread_args_t *args = (thread_args_t*)arg;
    volatile double sum = 0.0; 
    
    pthread_mutex_lock(&print_mutex);
    printf("[Поток %d] начал работу\n", args->thread_id);
    pthread_mutex_unlock(&print_mutex);

    for (long i = 0; i < args->iterations; i++) {
        sum += sqrt((double)i * 0.5 + 1.0);
    }
    *(args->result) = sum; 

    pthread_mutex_lock(&print_mutex);
    printf("[Поток %d] Закончил, сумма=%f\n", args->thread_id, sum);
    pthread_mutex_unlock(&print_mutex);

    return NULL;
}

double get_time_seconds() {
    struct timeval tv;
    gettimeofday(&tv, NULL);
    return tv.tv_sec + tv.tv_usec / 1e6;
}

double run_parallel(int threads_num, long total_iterations) {
    pthread_t *threads = malloc(threads_num * sizeof(pthread_t));
    thread_args_t *args = malloc(threads_num * sizeof(thread_args_t));
    volatile double *results = calloc(threads_num, sizeof(double));
    
    long iterations_per_thread = total_iterations / threads_num;
    
    double start = get_time_seconds();
    
    for (int i = 0; i < threads_num; i++) {
        args[i].thread_id = i;
        args[i].iterations = iterations_per_thread;
        args[i].result = &results[i];
        
        if (pthread_create(&threads[i], NULL, heavy_task, &args[i]) != 0) {
            fprintf(stderr, "pthread создание неудачно\n");
            exit(EXIT_FAILURE);
        }
    }
    
    for (int i = 0; i < threads_num; i++) {
        pthread_join(threads[i], NULL);
    }
    
    double end = get_time_seconds();
    
    free(threads);
    free(args);
    free((void*)results);
    
    return end - start;
}

double run_sequential(long total_iterations) {
    volatile double sum = 0.0;
    
    double start = get_time_seconds();
    
    for (long i = 0; i < total_iterations; i++) {
        sum += sqrt((double)i * 0.5 + 1.0);
    }
    double end = get_time_seconds();
 
    return end - start;
}

int main(int argc, char** argv) {

    int threads_num = atoi(argv[1]);
    long total_iterations = atol(argv[2]);

    double time_seq = run_sequential(total_iterations);
    printf("Последовательное время: %.4f сек\n\n", time_seq);
    
    double time_par = run_parallel(threads_num, total_iterations);
    printf("Параллельное время: %.4f сек\n\n", time_par);
    
    printf("Ускорение: %.2fx\n", time_seq / time_par);
    printf("Эффективность: %.1f%%\n", (time_seq / time_par / threads_num) * 100);
    
    pthread_mutex_destroy(&print_mutex);
    return EXIT_SUCCESS;
}