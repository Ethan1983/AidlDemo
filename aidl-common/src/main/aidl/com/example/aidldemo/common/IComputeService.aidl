package com.example.aidldemo.common;

interface IComputeService {
    /** Adds two integers. Blocking call across process boundary. */
    int add(int a, int b);
}
