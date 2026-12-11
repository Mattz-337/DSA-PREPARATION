
#include <stdio.h>

int main() {
    int count[4] = {0};
    int n, category;

    char names[4][20] = {
        "Syntax", "Logical", "Runtime", "Performance"
    };

    printf("Enter total number of bugs: ");
    scanf("%d", &n);

    printf("\n1. Syntax\n2. Logical\n");
    printf("3. Runtime\n4. Performance\n");

    for (int i = 0; i < n; i++) {
        printf("Enter category of bug %d: ", i + 1);
        scanf("%d", &category);

        if (category >= 1 && category <= 4)
            count[category - 1]++;
        else {
            printf("Invalid category. Try again.\n");
            i--;
        }
    }

    printf("\n--- BUG ANALYSIS REPORT ---\n");

    for (int i = 0; i < 4; i++)
        printf("%s bugs: %d\n", names[i], count[i]);

    return 0;
}
