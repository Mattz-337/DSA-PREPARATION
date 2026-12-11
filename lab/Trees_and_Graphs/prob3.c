
#include <stdio.h>
#include <limits.h>

#define N 5

char *cities[N] = {
    "City A", "City B", "City C", "City D", "City E"
};

int graph[N][N] = {
    {0, 45, 65,  0,  0},
    {45, 0, 35, 80,  0},
    {65, 35, 0,  0, 55},
    {0, 80,  0,  0, 40},
    {0,  0, 55, 40,  0}
};

void closestCities() {
    int minimum = INT_MAX;
    int a = -1, b = -1;

    for (int i = 0; i < N; i++) {
        for (int j = i + 1; j < N; j++) {
            if (graph[i][j] > 0 &&
                graph[i][j] < minimum) {

                minimum = graph[i][j];
                a = i;
                b = j;
            }
        }
    }

    if (a != -1) {
        printf("Closest cities: %s and %s\n",
               cities[a], cities[b]);
        printf("Distance: %d km\n", minimum);
    }
}

void printPath(int path[], int length) {
    for (int i = 0; i < length; i++) {
        printf("%s", cities[path[i]]);

        if (i < length - 1)
            printf(" -> ");
    }
}

void findPaths(int current, int destination,
               int visited[], int path[],
               int length, int distance,
               int *count) {

    visited[current] = 1;
    path[length++] = current;

    if (current == destination) {
        printf("Route %d: ", ++(*count));
        printPath(path, length);
        printf(" (%d km)\n", distance);
    }
    else {
        for (int i = 0; i < N; i++) {
            if (graph[current][i] > 0 && !visited[i]) {
                findPaths(i, destination, visited,
                          path, length,
                          distance + graph[current][i],
                          count);
            }
        }
    }

    visited[current] = 0;
}

void shortestRoute(int source, int destination) {
    int distance[N], visited[N] = {0};
    int parent[N];

    for (int i = 0; i < N; i++) {
        distance[i] = INT_MAX;
        parent[i] = -1;
    }

    distance[source] = 0;

    for (int step = 0; step < N; step++) {
        int u = -1;

        for (int i = 0; i < N; i++) {
            if (!visited[i] &&
                (u == -1 || distance[i] < distance[u]))
                u = i;
        }

        if (u == -1 || distance[u] == INT_MAX)
            break;

        visited[u] = 1;

        if (u == destination)
            break;

        for (int v = 0; v < N; v++) {
            if (!visited[v] && graph[u][v] > 0 &&
                distance[u] + graph[u][v] < distance[v]) {

                distance[v] = distance[u] + graph[u][v];
                parent[v] = u;
            }
        }
    }

    if (distance[destination] == INT_MAX) {
        printf("No route available.\n");
        return;
    }

    int route[N], length = 0;

    for (int v = destination; v != -1; v = parent[v])
        route[length++] = v;

    printf("\n--- SHORTEST ROUTE ---\n");

    for (int i = length - 1; i >= 0; i--) {
        printf("%s", cities[route[i]]);

        if (i > 0)
            printf(" -> ");
    }

    printf("\nMinimum distance: %d km\n",
           distance[destination]);
}

int main() {
    int source, destination;
    int visited[N] = {0}, path[N];
    int count = 0;

    printf("--- CITY ROUTE FINDER ---\n\n");

    closestCities();

    printf("\nAvailable cities:\n");

    for (int i = 0; i < N; i++)
        printf("%d. %s\n", i + 1, cities[i]);

    printf("\nEnter source city number: ");
    scanf("%d", &source);

    printf("Enter destination city number: ");
    scanf("%d", &destination);

    source--;
    destination--;

    if (source < 0 || source >= N ||
        destination < 0 || destination >= N) {
        printf("Invalid city selection.\n");
        return 1;
    }

    printf("\n--- AVAILABLE ROUTES ---\n");

    findPaths(source, destination, visited,
              path, 0, 0, &count);

    if (count == 0)
        printf("No routes found.\n");

    printf("\nTotal available routes: %d\n", count);

    shortestRoute(source, destination);

    return 0;
}
