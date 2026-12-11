
#include <stdio.h>

typedef struct {
    char title[50];
    char keyword[30];
    float rating;
} Movie;

int main() {
    Movie movies[30], temp;
    int n;

    printf("Enter number of movies: ");
    scanf("%d", &n);

    if (n < 1 || n > 30)
        return 1;

    for (int i = 0; i < n; i++) {
        printf("\nMovie %d\n", i + 1);

        printf("Title: ");
        scanf(" %49[^\n]", movies[i].title);

        printf("Review keyword: ");
        scanf("%29s", movies[i].keyword);

        printf("Rating: ");
        scanf("%f", &movies[i].rating);
    }

    // Bubble sort in descending order
    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - i - 1; j++) {
            if (movies[j].rating < movies[j + 1].rating) {
                temp = movies[j];
                movies[j] = movies[j + 1];
                movies[j + 1] = temp;
            }
        }
    }

    printf("\n--- RANKED MOVIE REVIEWS ---\n");

    for (int i = 0; i < n; i++) {
        printf("%d. %s | %s | %.1f/10\n",
               i + 1, movies[i].title,
               movies[i].keyword, movies[i].rating);
    }

    return 0;
}
