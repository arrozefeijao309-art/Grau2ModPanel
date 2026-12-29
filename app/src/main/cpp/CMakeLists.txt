cmake_minimum_required(VERSION 3.22.1)
project(grau2mod)

add_library(grau2mod SHARED
    native-lib.cpp
)

find_library(log-lib log)
target_link_libraries(grau2mod ${log-lib})
