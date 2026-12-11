
#include <stdio.h>

int main() {
    int sales[10][12];
    int products;

    printf("Enter number of products: ");
    scanf("%d", &products);

    if (products < 1 || products > 10)
        return 1;

    for (int i = 0; i < products; i++) {
        printf("Enter 12 monthly sales for product %d:\n", i + 1);

        for (int j = 0; j < 12; j++)
            scanf("%d", &sales[i][j]);
    }

    printf("\n--- SALES PERFORMANCE ---\n");

    for (int i = 0; i < products; i++) {
        int quarter[4] = {0};
        int annual = 0;

        for (int j = 0; j < 12; j++) {
            quarter[j / 3] += sales[i][j];
            annual += sales[i][j];
        }

        printf("\nProduct %d\n", i + 1);

        for (int q = 0; q < 4; q++)
            printf("Quarter %d: %d\n", q + 1, quarter[q]);

        printf("Annual sales: %d\n", annual);
    }

    return 0;
}
