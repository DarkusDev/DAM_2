VOCALES = "aeiouáéíóúü"

def contar_vocales(cadena):
    contador = 0
    for letra in cadena:
        if letra.lower() in VOCALES:
            contador += 1
    return contador


def contar_vocales_recursiva(cadena):
    # Caso base: una cadena vacía no tiene vocales
    if cadena == "":
        return 0
    # Caso recursivo: 1 si el primer carácter es vocal (0 si no) + las vocales del resto
    if cadena[0].lower() in VOCALES:
        return 1 + contar_vocales_recursiva(cadena[1:])
    else:
        return contar_vocales_recursiva(cadena[1:])


# Programa principal
texto = input("Introduce un texto: ")
print("Vocales (iterativa):", contar_vocales(texto))
print("Vocales (recursiva):", contar_vocales_recursiva(texto))