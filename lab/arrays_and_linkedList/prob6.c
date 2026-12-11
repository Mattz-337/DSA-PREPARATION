
#include <stdio.h>
#include <string.h>

int main() {
    char products[30][40], tempName[40];
    int delays[30], n, temp;

    printf("Enter number of products: ");
    scanf("%d", &n);

    if (n < 1 || n > 30)
        return 1;

    for (int i = 0; i < n; i++) {
        printf("Enter product and delay in days: ");
        scanf("%39s %d", products[i], &delays[i]);
    }

    // Selection sort
    for (int i = 0; i < n - 1; i++) {
        int largest = i;

        for (int j = i + 1; j < n; j++) {
            if (delays[j] > delays[largest])
                largest = j;
        }

        temp = delays[i];
        delays[i] = delays[largest];
        delays[largest] = temp;

        strcpy(tempName, products[i]);
        strcpy(products[i], products[largest]);
        strcpy(products[largest], tempName);
    }

    printf("\n--- TOP SUPPLY CHAIN BOTTLENECKS ---\n");

    for (int i = 0; i < n && i < 3; i++)
        printf("%d. %s : %d days\n",
               i + 1, products[i], delays[i]);

    return 0;
}
