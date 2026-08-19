#ifndef MY_VECTOR_H
#define MY_VECTOR_H

// A simple vector implementation for the Algorithms Lab
template <typename T>
struct MyVector {
    T data[500]; // Max 500 items is enough for up to 8 disks (255 moves)
    int count;

    MyVector() { count = 0; }
    MyVector(int initial_size) { count = initial_size; }

    int size() { return count; }
    void clear() { count = 0; }
    void push_back(T val) { data[count++] = val; }
    void pop_back() { count--; }
    T back() { return data[count - 1]; }
    T& operator[](int index) { return data[index]; }
    void resize(int new_size) { count = new_size; }
};

// A simple pair implementation
template <typename T1, typename T2>
struct MyPair {
    T1 first;
    T2 second;
};

#endif
