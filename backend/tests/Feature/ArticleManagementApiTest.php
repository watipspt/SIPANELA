<?php

namespace Tests\Feature;

use App\Models\Artikel;
use App\Models\KategoriArtikel;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

class ArticleManagementApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_petugas_only_lists_and_opens_articles_they_created(): void
    {
        $petugas = User::factory()->create(['role' => 'petugas']);
        $anotherPetugas = User::factory()->create(['role' => 'petugas']);
        $category = $this->createCategory();
        $ownArticle = $this->createArticle($petugas, $category);
        $otherArticle = $this->createArticle($anotherPetugas, $category);

        $this->actingAs($petugas, 'web')
            ->getJson('/api/articles')
            ->assertOk()
            ->assertJsonCount(1, 'data.articles')
            ->assertJsonPath('data.articles.0.id_artikel', $ownArticle->id_artikel);

        $this->actingAs($petugas, 'web')
            ->getJson('/api/articles/'.$otherArticle->id_artikel)
            ->assertNotFound();

        $this->actingAs($petugas, 'web')
            ->get('/api/articles/'.$otherArticle->id_artikel.'/image', ['Accept' => 'application/json'])
            ->assertNotFound();
    }

    public function test_superadmin_can_list_articles_from_all_petugas(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $firstPetugas = User::factory()->create(['role' => 'petugas']);
        $secondPetugas = User::factory()->create(['role' => 'petugas']);
        $category = $this->createCategory();
        $this->createArticle($firstPetugas, $category);
        $this->createArticle($secondPetugas, $category);

        $this->actingAs($superadmin, 'web')
            ->getJson('/api/articles')
            ->assertOk()
            ->assertJsonCount(2, 'data.articles');
    }

    public function test_public_education_endpoint_returns_only_public_articles_and_images(): void
    {
        Storage::fake('local');
        Storage::disk('local')->put('articles/public.jpg', 'public thumbnail');
        $author = User::factory()->create(['role' => 'petugas']);
        $category = $this->createCategory();
        $publicArticle = $this->createArticle($author, $category, true, 'articles/public.jpg');
        $draftArticle = $this->createArticle($author, $category);

        $this->getJson('/api/public/articles')
            ->assertOk()
            ->assertJsonCount(1, 'data.articles')
            ->assertJsonPath('data.articles.0.id_artikel', $publicArticle->id_artikel)
            ->assertJsonPath('data.articles.0.image_url', '/public/articles/'.$publicArticle->id_artikel.'/image');

        $this->get('/api/public/articles/'.$publicArticle->id_artikel.'/image')
            ->assertOk();

        $this->getJson('/api/public/articles/'.$draftArticle->id_artikel.'/image')
            ->assertNotFound();
    }

    public function test_public_article_detail_returns_published_article_only(): void
    {
        $author = User::factory()->create(['role' => 'petugas']);
        $category = $this->createCategory();
        $publicArticle = $this->createArticle($author, $category, true);
        $draftArticle = $this->createArticle($author, $category);

        $this->getJson('/api/public/articles/'.$publicArticle->id_artikel)
            ->assertOk()
            ->assertJsonPath('data.article.id_artikel', $publicArticle->id_artikel)
            ->assertJsonPath('data.article.judul', $publicArticle->judul);

        $this->getJson('/api/public/articles/'.$draftArticle->id_artikel)
            ->assertNotFound();
    }

    public function test_petugas_article_creation_defaults_to_private_and_cannot_change_visibility(): void
    {
        Storage::fake('local');
        $petugas = User::factory()->create(['role' => 'petugas']);
        $category = $this->createCategory();

        $response = $this->actingAs($petugas, 'web')
            ->post('/api/articles', [
                'judul' => 'Artikel Petugas',
                'id_category' => $category->id_category,
                'deskripsi' => 'Isi artikel edukasi.',
                'thumbnail' => UploadedFile::fake()->image('thumbnail.jpg'),
            ], ['Accept' => 'application/json']);

        $response->assertCreated()
            ->assertJsonPath('data.article.visibility', 'privasi');

        $articleId = $response->json('data.article.id_artikel');
        $this->assertDatabaseHas('artikel', [
            'id_artikel' => $articleId,
            'id_user' => $petugas->getKey(),
            'is_public' => false,
        ]);

        $this->actingAs($petugas, 'web')
            ->putJson('/api/articles/'.$articleId, ['visibility' => 'publik'])
            ->assertUnprocessable()
            ->assertJsonStructure(['data' => ['errors' => ['visibility']]]);

        $this->assertDatabaseHas('artikel', [
            'id_artikel' => $articleId,
            'is_public' => false,
        ]);
    }

    public function test_superadmin_can_change_article_visibility(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $petugas = User::factory()->create(['role' => 'petugas']);
        $article = $this->createArticle($petugas, $this->createCategory());

        $this->actingAs($superadmin, 'web')
            ->putJson('/api/articles/'.$article->id_artikel, ['visibility' => 'publik'])
            ->assertOk()
            ->assertJsonPath('data.article.visibility', 'publik');

        $this->assertDatabaseHas('artikel', [
            'id_artikel' => $article->id_artikel,
            'is_public' => true,
        ]);
    }

    private function createCategory(): KategoriArtikel
    {
        return KategoriArtikel::query()->create([
            'nama_kategori' => 'Edukasi',
        ]);
    }

    private function createArticle(
        User $author,
        KategoriArtikel $category,
        bool $isPublic = false,
        string $imagePath = 'articles/thumbnail.jpg',
    ): Artikel
    {
        return Artikel::query()->create([
            'id_user' => $author->getKey(),
            'id_category' => $category->id_category,
            'judul' => 'Artikel edukasi',
            'deskripsi' => 'Isi artikel edukasi.',
            'file_foto' => $imagePath,
            'tanggal_upload' => now(),
            'is_public' => $isPublic,
        ]);
    }
}
