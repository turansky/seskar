package seskar.compiler.union.extensions

import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.extensions.FirDeclarationGenerationExtension
import org.jetbrains.kotlin.fir.extensions.NestedClassGenerationContext
import org.jetbrains.kotlin.fir.extensions.predicateBasedProvider
import org.jetbrains.kotlin.fir.plugin.createCompanionObject
import org.jetbrains.kotlin.fir.symbols.SymbolInternals
import org.jetbrains.kotlin.fir.symbols.impl.FirClassLikeSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirClassSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirRegularClassSymbol
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.SpecialNames
import seskar.compiler.common.backend.SeskarPluginKey
import seskar.compiler.jsany.extensions.jsAnyClassLikeType

internal class UnionCompanionGenerationExtension(session: FirSession) :
    FirDeclarationGenerationExtension(session) {

    private val matchedInterfaces by lazy {
        session.predicateBasedProvider
            .getSymbolsByPredicate(UnionPredicates.AnnotatedWithUnion.LOOKUP)
            .filterIsInstance<FirRegularClassSymbol>()
            .toSet()
    }

    private val FirClassLikeSymbol<*>.isUnion: Boolean
        get() = this is FirRegularClassSymbol
                && this in matchedInterfaces

    override fun getNestedClassifiersNames(
        classSymbol: FirClassSymbol<*>,
        context: NestedClassGenerationContext,
    ): Set<Name> {
        return if (classSymbol.isUnion)
            setOf(SpecialNames.DEFAULT_NAME_FOR_COMPANION_OBJECT)
        else
            emptySet()
    }

    override fun generateNestedClassLikeDeclaration(
        owner: FirClassSymbol<*>,
        name: Name,
        context: NestedClassGenerationContext,
    ): FirClassLikeSymbol<*>? {
        return if (
            owner is FirRegularClassSymbol &&
            owner.isUnion &&
            name == SpecialNames.DEFAULT_NAME_FOR_COMPANION_OBJECT
        ) generateCompanionDeclaration(owner)
        else null
    }

    private fun generateCompanionDeclaration(
        owner: FirRegularClassSymbol,
    ): FirRegularClassSymbol? {
        @OptIn(SymbolInternals::class)
        if (owner.companionObjectSymbol != null) {
            return null
        }

        return createCompanionObject(owner, SeskarPluginKey) {
            status {
                isExternal = true
            }

            superType(jsAnyClassLikeType())
        }.symbol
    }
}

