cmake_minimum_required(VERSION 3.16)
project(sakura_bedrock_modules LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

file(GLOB_RECURSE BEDROCK_MODULE_SOURCES CONFIGURE_DEPENDS
    "${CMAKE_CURRENT_SOURCE_DIR}/modules-modern/*.cpp"
    "${CMAKE_CURRENT_SOURCE_DIR}/modules-anarchy/*.cpp")

add_library(sakura_bedrock_modules STATIC
    src/Runtime.cpp
    ${BEDROCK_MODULE_SOURCES})
target_include_directories(sakura_bedrock_modules PUBLIC
    "${CMAKE_CURRENT_SOURCE_DIR}/include"
    "${CMAKE_CURRENT_SOURCE_DIR}/modules-modern"
    "${CMAKE_CURRENT_SOURCE_DIR}/modules-anarchy")

include(CTest)
if(BUILD_TESTING)
    add_executable(bedrock_catalog_smoke tests/CatalogSmoke.cpp)
    target_link_libraries(bedrock_catalog_smoke PRIVATE sakura_bedrock_modules)
    add_test(NAME bedrock_catalog_smoke COMMAND bedrock_catalog_smoke)
endif()
