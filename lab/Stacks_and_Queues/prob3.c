
#include <stdio.h>
#include <ctype.h>

char operators[100];
int top = -1;

int priority(char ch) {
    switch (ch) {
        case '^': return 3;
        case '*':
        case '/': return 2;
        case '+':
        case '-': return 1;
        default: return 0;
    }
}

int main() {
    char infix[100], postfix[100];
    int k = 0;

    printf("Enter infix expression: ");
    fgets(infix, sizeof(infix), stdin);

    for (int i = 0; infix[i]; i++) {
        char ch = infix[i];

        if (isspace(ch))
            continue;

        if (isalnum(ch))
            postfix[k++] = ch;

        else if (ch == '(')
            operators[++top] = ch;

        else if (ch == ')') {
            while (top >= 0 && operators[top] != '(')
                postfix[k++] = operators[top--];

            if (top < 0) {
                printf("Invalid parentheses.\n");
                return 1;
            }

            top--;
        }
        else if (priority(ch)) {
            while (top >= 0 && operators[top] != '(' &&
                  (priority(operators[top]) > priority(ch) ||
                  (priority(operators[top]) == priority(ch)
                   && ch != '^')))
                postfix[k++] = operators[top--];

            operators[++top] = ch;
        }
        else {
            printf("Invalid character.\n");
            return 1;
        }
    }

    while (top >= 0) {
        if (operators[top] == '(') {
            printf("Invalid parentheses.\n");
            return 1;
        }

        postfix[k++] = operators[top--];
    }

    postfix[k] = '\0';

    printf("Postfix expression: %s\n", postfix);

    return 0;
}
