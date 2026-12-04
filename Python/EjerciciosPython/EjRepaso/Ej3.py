def estadisticas (numeros):
    if len(numeros) < 1:
        return (0, None)

    media = sum(numeros) / len(numeros)
    valorMaximo = max(numeros)

    return(media, valorMaximo)


print(estadisticas([3, 7, 2, 9]))