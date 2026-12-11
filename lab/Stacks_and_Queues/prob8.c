
#include <stdio.h>

int isBalanced(char expression[]) {
    char stack[200];
    int top = -1;

    for (int i = 0; expression[i]; i++) {
        char c = expression[i];

        if (c == '(' || c == '[' || c == '{')
            stack[++top] = c;

        else if (c == ')' || c == ']' || c == '}') {
            if (top == -1)
                return 0;

            char open = stack[top--];

            if ((c == ')' && open != '(') ||
                (c == ']' && open != '[') ||
                (c == '}' && open != '{'))
                return 0;
        }
    }

    return top == -1;
}

int main() {
    char expression[200];

    printf("Enter expression: ");
    fgets(expression, sizeof(expression), stdin);

    if (isBalanced(expression))
        printf("Valid: Parentheses are balanced.\n");
    else
        printf("Invalid: Parentheses are not balanced.\n");

    return 0;
}
