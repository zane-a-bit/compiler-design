// Sample C program for testing the compiler
int add(int a, int b) {
    int result = a + b;
    return result;
}

int factorial(int n) {
    if (n <= 1) {
        return 1;
    } else {
        return n * factorial(n - 1);
    }
}

int main() {
    int x = 5;
    int y = 10;
    int sum;
    int fact;
    
    sum = add(x, y);
    fact = factorial(x);
    
    int i;
    for (i = 0; i < x; i = i + 1) {
        sum = sum + i;
    }
    
    while (x > 0) {
        x = x - 1;
    }
    
    do {
        y = y + 1;
    } while (y < 20);
    
    return 0;
}
