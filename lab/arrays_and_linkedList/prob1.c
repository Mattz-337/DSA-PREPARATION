
#include <stdio.h>

int main() {
    int id[50], stock[50];
    float price[50];
    int n, search, found = 0;

    printf("Enter number of products: ");
    scanf("%d", &n);

    if (n < 1 || n > 50)
        return 1;

    for (int i = 0; i < n; i++) {
        printf("Enter product ID, stock and price: ");
        scanf("%d %d %f", &id[i], &stock[i], &price[i]);
    }

    printf("\n--- INVENTORY DETAILS ---\n");
    printf("ID\tStock\tPrice\n");

    for (int i = 0; i < n; i++)
        printf("%d\t%d\t%.2f\n", id[i], stock[i], price[i]);

    printf("\nEnter product ID to update: ");
    scanf("%d", &search);

    for (int i = 0; i < n; i++) {
        if (id[i] == search) {
            printf("Current stock: %d\n", stock[i]);
            printf("Enter new stock: ");
            scanf("%d", &stock[i]);
            printf("Updated stock: %d\n", stock[i]);
            found = 1;
            break;
        }
    }

    if (!found)
        printf("Product not found.\n");

    return 0;
}
