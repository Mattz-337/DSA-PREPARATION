
#include <stdio.h>
#include <string.h>

#define SIZE 201

int main() {
    char queue[SIZE][32];
    char current[32];
    int front = 0, rear = 0, n;

    printf("Enter N: ");
    scanf("%d", &n);

    if (n < 1 || n > 100) {
        printf("Enter a number between 1 and 100.\n");
        return 1;
    }

    strcpy(queue[rear++], "1");

    printf("\nDecimal\tBinary\n");

    for (int i = 1; i <= n; i++) {
        strcpy(current, queue[front++]);

        printf("%d\t%s\n", i, current);

        strcpy(queue[rear], current);
        strcat(queue[rear++], "0");

        strcpy(queue[rear], current);
        strcat(queue[rear++], "1");
    }

    return 0;
}
